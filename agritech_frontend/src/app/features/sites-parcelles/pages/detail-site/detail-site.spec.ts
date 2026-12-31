import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DetailSite } from './detail-site';

describe('DetailSite', () => {
  let component: DetailSite;
  let fixture: ComponentFixture<DetailSite>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DetailSite],
    }).compileComponents();

    fixture = TestBed.createComponent(DetailSite);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
